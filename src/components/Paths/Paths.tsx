import React, {FC, useEffect, useState} from 'react';
import "./Paths.css";
import {feedbackToProps, StateProps, stateToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Path} from "../../http/httpTypes";
import {delPath, getPaths} from "../../http/http";
import {Button, TextField} from "@material-ui/core";
import GeneralServices from './../../services/GeneralServices.json'

interface IProps extends RouteComponentProps<any>, StateProps {
}

const Paths: FC<IProps> = (props) => {

    const [paths, setPaths] = useState<Path[]>([])
    const [search, setSearch] = useState<string>('')
    const [deleted, setDeleted] = useState<number>(-1)

    useEffect(() => {
        if (props.token !== '')
            getPaths(props.token, 'owner', props.user, 'title', props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                }
            )
    }, [props.token])

    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }

    const handleSearch = () => {
        getPaths(props.token, 'title', search, 'owner', props.idiom.idiom).then(
            response => {
                setPaths(response.data.content)
            }
        )
    }
    const handleButton = (id: number) => {
        props.history.push(GeneralServices.paths.map + "/" + id)
    }

    const createNew = () => {
        props.history.push(GeneralServices.paths.map)
    }


    const deletePath = (id: number, index: number) => {
        if (props.token !== '')
            delPath(props.token, id, props.idiom.idiom).then(
                response => {
                    setDeleted(index)
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.paths.deleted})
                },
                err => {
                }
            )
    }

    useEffect(() => {
        paths.splice(deleted, 1)
        setDeleted(-1)
    }, [deleted])

    const seeAll = () => {
        getPaths(props.token, null, '', 'owner', props.idiom.idiom).then(
            response => {
                setPaths(response.data.content)
            }
        )
    }

    return (
        <div className="paths-wrapper">
            <p className='welcome-wrapper'>{props.idiom.paths.welcome}</p>
            <div className='paths-input-wrapper'>
                <TextField onChange={handleTextfield} className='textfield-input-wrapper'
                           label={props.idiom.paths.search}/>
                <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
                <Button onClick={seeAll} className='button-input-wrapper'>{props.idiom.paths.seeAll}</Button>
                <Button onClick={createNew} className='button-input-wrapper'>{props.idiom.paths.create}</Button>
            </div>
            {paths.map((p: Path, index: number) => (
                <div className='path-details-wrapper'>
                    <div className='path-flex-wrapper'>
                        <div className='path-text-wrapper'>
                            <div>
                                <span className='path-text-lines-wrapper'>{props.idiom.paths.title}</span>
                                <span className='path-text-data-wrapper'>{p.title}</span>
                            </div>
                            <div>
                                <span className='path-text-lines-wrapper'>{props.idiom.paths.description}</span>
                                <span className='path-text-data-wrapper'>{p.description}</span>
                            </div>
                        </div>
                        <div className='paths-buttons-wrapper'>
                            <Button className='go-button-wrapper' onClick={() => handleButton(p.id)}>GOTO</Button>
                            <br/>
                            <Button disabled={props.user !== p.owner} className='go-button-wrapper' onClick={() => deletePath(p.id, index)}>DELETE</Button>
                        </div>
                    </div>
                </div>
            ))}
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Paths)
