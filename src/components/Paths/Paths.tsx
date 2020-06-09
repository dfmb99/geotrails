import React, {FC, useEffect, useState} from 'react';
import "./Paths.css";
import {feedbackToProps, StateProps, stateToProps} from "../../../src/store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Path} from "../../http/httpTypes";
import {delPath, getPaths} from "../../http/http";
import Logotipo from "../../assets/Logotipo.svg"
import {
    Avatar,
    Button,
    Card,
    CardActions,
    CardContent,
    CardHeader,
    CardMedia,
    Collapse,
    IconButton,
    TextField
} from "@material-ui/core";
import GeneralServices from './../../services/GeneralServices.json'
import {MdArrowBack, MdArrowForward,
        MdDelete, MdExplore,
        MdExpandMore,MdExpandLess,
        MdFavorite} from "react-icons/md";

interface IProps extends RouteComponentProps<any>, StateProps {
}

export interface ICard {
    expand: boolean
    title: string
}

export interface IDiff {
    dif: string
    title: string
}

const Paths: FC<IProps> = (props) => {

    const [paths, setPaths] = useState<Path[]>([])
    const [search, setSearch] = useState<string>('')
    const [deleted, setDeleted] = useState<number>(-1)
    const [expanded, setExpanded] = useState<ICard>({expand: false, title: ''});
    const [page, setPage] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)
    const [elements, setElements] = useState<number>(9)

    useEffect(() => {
        if (props.token !== '')
            getPaths(props.token, 'owner', props.user, 'title', page, elements, props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                    console.log(response.data.content)

                }
            )
    }, [props.token])


    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }


    const handleSearch = () => {
        if (search !== '' && search !== undefined)
            getPaths(props.token, 'title', search, 'owner', page, elements, props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                }
            )
        else seeAll(0)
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


    const seeAll = (p: number) => {
        if (p >= 0)
            getPaths(props.token, null, '', 'owner', p, elements, props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                    setTotal(response.data.total)
                    setPage(p)
                }
            )
    }

    const seeTop = (p: number) => {
        if (p >= 0)
            getPaths(props.token, null, '', 'rating', p, elements, props.idiom.idiom).then(
                response => {
                    setPaths(response.data.content)
                    setTotal(response.data.total)
                    setPage(p)
                }
            )
    }


    const handleExpandClick = (t: string) => {
        setExpanded({expand: !expanded.expand, title: t});
    };


    const getDiff = (diff: number) => {
        switch (diff) {
            case 1:
                return props.idiom.path.diffEasy
            case 2:
                return props.idiom.path.diffMedium
            case 3:
                return props.idiom.path.diffHard

        }
    }


    const asString = (array: string[]) : string => {
        let result : string = ''
        array.forEach( (s) => {
            result += s + ', '
        })
        result = result.substring(0, result.length-2)
        return result
    }


    return (
        <div className="paths-wrapper">
            <p className='welcome-wrapper'>{props.idiom.paths.welcome}</p>
            <div className='paths-input-wrapper'>
                <TextField onChange={handleTextfield} className='textfield-input-wrapper'
                           label={props.idiom.paths.search}/>
                <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
                <Button onClick={() => seeAll(0)} className='button-input-wrapper'>{props.idiom.paths.seeAll}</Button>
                {/*   <Button onClick={() => seeTop(0)} className='button-input-wrapper'>Top</Button> */}
                <Button onClick={createNew} className='button-input-wrapper'>{props.idiom.paths.create}</Button>
            </div>
            <div className='cards-wrapper'>
                {paths.map((p: Path, index: number) => (
                    <Card className='card-wrapper'>
                        <CardHeader
                            avatar={
                                <Avatar aria-label="recipe" className='card-header-avatar-wrapper'>
                                    {p.owner.charAt(0)}
                                </Avatar>
                            }
                            title={
                                <h6 className='card-header-title-wrapper'>
                                    {p.title}
                                </h6>
                            }
                            subheader={p.owner}
                        >
                        </CardHeader>
                        <CardMedia className='card-media' title={p.title}
                                   image={p.photos !== undefined ? p.photos[0] : Logotipo}/>
                        <CardContent className='card-content-wrapper'>
                                <b>{props.idiom.path.distance}: </b>
                                {p.euclidean !== undefined ?
                                    <>
                                        {p.euclidean.toFixed(2)} km
                                    </>
                                    :
                                    null}<p/>
                                <b>{props.idiom.path.difficulty}: </b> {getDiff(p.diff)}<p/>
                                <b>{props.idiom.path.rating}: </b> {p.rating} <p/>
                                <div className='card-topics-wrapper'>
                                    <b>{props.idiom.path.topics}: </b>
                                    {asString(p.topics)}<p/>
                                </div>
                                <Collapse in={expanded.expand && expanded.title === p.title}
                                           unmountOnExit>
                                    <CardContent>
                                        <div className='card-details-wrapper'>{p.description}</div>
                                    </CardContent>
                                </Collapse>
                                <IconButton className='card-content-collapse-button'
                                            onClick={() => handleExpandClick(p.title)}
                                            aria-expanded={expanded.expand}
                                            aria-label="show more">
                                    {expanded.expand && expanded.title === p.title ? <MdExpandLess/> : <MdExpandMore/>}
                                </IconButton>
                        </CardContent>
                        <CardActions disableSpacing className='card-actions-wrapper'>
                                <Button className='go-button-wrapper'
                                        onClick={() => handleButton(p.id)}><MdExplore className='icon-button'/>
                                    {props.idiom.path.open}</Button>
                                {props.user === p.owner ?
                                    <Button className='go-button-wrapper'
                                            onClick={() => deletePath(p.id, index)}><MdDelete className='icon-button'/>
                                        {props.idiom.path.delete}</Button>
                                    :
                                    <Button><MdFavorite className='icon-button'/></Button>}
                        </CardActions>
                    </Card>
                ))}
            </div>
            <div className='paging-wrapper'>
                {total > elements ?
                    <>
                        {total <= (page + 1) * elements ?
                            <Button className='page-wrapper' onClick={() => seeAll(page - 1)}>
                                <MdArrowBack className='icon-button'/> {props.idiom.path.back} </Button>
                            : null}

                        {total > (page + 1) * elements ?
                            <>
                                <Button className='page-wrapper' onClick={() => seeAll(page - 1)}>
                                    <MdArrowBack className='icon-button'/> {props.idiom.path.back} </Button>
                                <Button className='page-wrapper' onClick={() => seeAll(page + 1)}>
                                    {props.idiom.path.more} <MdArrowForward className='icon-button'/></Button>
                            </>
                            : null}
                    </>
                    : null}
            </div>
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Paths)
