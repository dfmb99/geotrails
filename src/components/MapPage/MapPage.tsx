
import {Button, Form, InputGroup,Dropdown } from 'react-bootstrap';
import React, {FC, useCallback, useEffect, useState} from 'react';
import GoogleMapReact, {ClickEventValue} from 'google-map-react';
import { StateProps, stateToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import GeneralServices from "../../../src/services/GeneralServices.json";
import Marker from "../Marker/Marker";
import {LatLng, Path,PathForm} from "../../http/httpTypes";
import "./MapPage.css";
import {postPath} from "../../http/http";
import {RouteComponentProps} from "react-router";
import AutoSnackbar, {AutoSnackbarProps} from "../utils/AutoSnackbar";




interface IProps extends StateProps, RouteComponentProps<any> {

}

interface Changed {
    title: boolean
    desc: boolean
}
const MapPage : FC<IProps> = (props)=> {
    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"
    const TOPICS = "TOPICS_GROUP"
    const DIFFICULTY = "DIFFICULTY_GROUP"

    const[path,setPath] = useState<Path>({id : 0, owner: "", title: "", topics: [], points:[]})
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

    const handleClick = (event:ClickEventValue) =>{
        if(path.points.length < 2)
            setPath({...path,points:[...path.points,{lat : event.lat , lng:event.lng}]});
        else
            setSnackbar({...snackbar, open: true, type: "warning", message: props.idiom.path.maxed})
    }

    const handleMarker = (index: number)=>{
        path.points.splice(index,1);
        setPath({...path,points:path.points})
    }

    const onKeyPress = (event: any) => {
        if (event.key === 'Enter' && validForm.title !== '' && validForm.desc !== ''){

        }

    }
    const checkValidity = (event : any) =>{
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
        postPath(props.token,path).then(
            response => {
                props.history.push(GeneralServices.paths.pathpage);
            },
            err => {
                alert("Error creating path")
            }
        )
    }

  return (


      <div className = "mapPage-modal-wrapper">
              <div className = "mapPage-modal-inputs-wrapper" >
                  <Form>
                      <Form.Row >
                      <Form.Group controlId={TITLE} style={{width : "50%"}}>
                          <Form.Label>{props.idiom.path.title}</Form.Label>
                          <Form.Control type="username" maxLength = {12} placeholder={props.idiom.path.titleBar}
                                        onChange={(event: any) => checkValidity(event)}/>
                      </Form.Group>
                          <Form.Group controlId = {TOPICS} style={{width : "50%"}}>
                                <Form.Label>{props.idiom.path.topics}</Form.Label>
                              <Form.Control as = "textarea" placeholder = {props.idiom.path.topicsBar}/>
                          </Form.Group>
                      </Form.Row>
                      <Form.Row>
                      <Form.Group controlId={DESCRIPTION} style={{width : "50%"}}>
                          <Form.Label>{props.idiom.path.desc}</Form.Label>
                          <Form.Control as="textarea" rows = {3} maxLength = {500} placeholder={props.idiom.path.descBar}
                                        onChange={(event: any) => checkValidity(event)} />
                      </Form.Group>
                      </Form.Row>

                  </Form>
              </div>

              <div className = 'mapPage-buttons-wrapper'>
                  <Button  type="submit" onClick = {submit}>
                      {props.idiom.path.submit}
                  </Button>
              </div>


        <div style={{ height: '100vh', width: '90%', marginLeft: '10vh',border:'4.5px solid #3e8e41'}}>
            <GoogleMapReact
                bootstrapURLKeys={{ key: GeneralServices.apiKeys.mapsJs}}
                defaultCenter={{lat:38.767130, lng:-9.101929}}
                defaultZoom={7.5}
                onClick={(event:ClickEventValue) => handleClick(event)}
            >

                {path.points.map((p,index)=>(
                    <Marker lat = {p.lat} lng = {p.lng}
                    onClick={()=> handleMarker(index)}/>
                ))}

            </GoogleMapReact>
        </div>
        <AutoSnackbar callback={snackbarCallbackFunction} {...snackbar} />
      </div>
    );
}

export default connect(stateToProps)(MapPage);
