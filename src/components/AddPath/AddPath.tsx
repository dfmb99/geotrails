import {Button, Form} from 'react-bootstrap';
import React, {CSSProperties, FC, useCallback, useState} from 'react';
import {StateProps, stateToProps} from "../../../src/store/appStore";
import GeneralServices from "../../../src/services/GeneralServices.json";
import {Path, PathForm} from "../../http/httpTypes";
import "./AddPath.css";
import {postPath} from "../../http/http";
import {RouteComponentProps} from "react-router";
import AutoSnackbar, {AutoSnackbarProps} from "../../utils/AutoSnackbar";
import {connect} from "react-redux";
import Map from './../../utils/Map'
import {Chip} from "@material-ui/core";

interface IProps extends StateProps, RouteComponentProps<any> {

}

interface Changed {
    title: boolean
    desc: boolean
}

const ChipStyle : CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    border: 'solid',
    borderWidth: '1px',
    color: '#3e8e41'
}

const AddPath: FC<IProps> = (props) => {
    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"
    const TOPICS = "TOPICS_GROUP"
    const DIFFICULTY = "DIFFICULTY_GROUP"

    const [path, setPath] = useState<Path>({id: 0, owner: "", title: "", topics: [], points: []})
    const [open, setOpen] = useState<boolean>(false)
    const [hasChanged, setHasChanged] = useState<Changed>({title: false, desc: false})
    const [validForm, setValidForm] = useState<PathForm>({title: '', desc: ''})
    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
    )

    const handleClick = (event: any) => {
        if (path.points.length < 2)
            setPath({...path, points: [...path.points, {lat: event.latLng.lat(), lng: event.latLng.lng()}]});
        else
            setSnackbar({...snackbar, open: true, type: "warning", message: props.idiom.path.maxed})
    }

    const handleMarker = (index: number) => {
        path.points.splice(index, 1);
        setPath({...path, points: path.points})
    }

    const onKeyPress = (event: any) => {
        if (event.key === 'Enter' && validForm.title !== '' && validForm.desc !== '') {

        }

    }
    const checkValidity = (event: any) => {
        event.preventDefault()
        event.stopPropagation()
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case TITLE:
                setHasChanged({...hasChanged, title: true})
                if (value !== '')
                    setValidForm({...validForm, title: value as string})
                else
                    setValidForm({...validForm, title: ''})
                break;
            case DESCRIPTION:
                setHasChanged({...hasChanged, desc: true})
                if (value !== '')
                    setValidForm({...validForm, desc: value as string})
                else
                    setValidForm({...validForm, desc: ''})

        }
    }
    const submit = () => {
        postPath(props.token, path).then(
            response => {
                cancel()
            },
            err => {
                alert("Error creating path")
            }
        )
    }

    const cancel = () => {
        props.history.push(GeneralServices.paths.paths)
    }

    const handleTopic = (event: any) => {
        if (event.key === 'Enter') {
            const val = event.target.value
            setPath({...path, topics: [...path.topics, val]})
            event.target.value = ''
        }
    }

    const deleteTopic = (index: number) => {
        path.topics.splice(index, 1)
        setPath({...path, topics: path.topics})
    }

    return (
        <div className="add-path-wrapper">
                <Form>
                    <Form.Group controlId={TITLE}>
                        <Form.Label>{props.idiom.path.title}</Form.Label>
                        <Form.Control type="username" placeholder={props.idiom.path.titleBar}
                                      onChange={(event: any) => checkValidity(event)}/>
                    </Form.Group>
                    <p className='intro-text-wrapper'>{props.idiom.path.text}</p>
                    <Map markers={path.points} googleMapURL={GeneralServices.apiKeys.mapsJs} onClick={handleClick}
                         containerElement={<div style={{height: `80vh`, width: '100%', margin: '0 auto'}}/>}
                         markerHandler={handleMarker}
                         mapElement={<div style={{height: `100%`}}/>} loadingElement={<div style={{height: `100%`}}/>}/>
                    <Form.Group controlId={TOPICS}>
                        <Form.Label>{props.idiom.path.topics}</Form.Label>
                        <Form.Control style={{resize: 'none'}} placeholder={props.idiom.path.topicsBar}
                                      onKeyPress={(event: any) => handleTopic(event)}/>
                        <div>
                            <Chip style={ChipStyle} label={props.idiom.path.example}/>
                            {path.topics.map((t, index) => (
                                <Chip onDelete={() => deleteTopic(index)} style={ChipStyle} label={t}/>
                            ))}
                        </div>
                    </Form.Group>
                    <Form.Group controlId={DESCRIPTION}>
                        <Form.Label>{props.idiom.path.desc}</Form.Label>
                        <Form.Control as="textarea" rows={3} maxLength={500} style={{resize: 'none'}}
                                      placeholder={props.idiom.path.descBar}
                                      onChange={(event: any) => checkValidity(event)}>

                        </Form.Control>
                    </Form.Group>
                </Form>
            <div className='add-path-buttons-wrapper'>
                <Button className='add-path-confirm-button' onClick={submit}>
                    {props.idiom.path.submit}
                </Button>
                <Button className='add-path-cancel-button' onClick={cancel}>
                    {props.idiom.path.cancel}
                </Button>
            </div>
            <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar} />
        </div>
    );
}

export default connect(stateToProps)(AddPath);
